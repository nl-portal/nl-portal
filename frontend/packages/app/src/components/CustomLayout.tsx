/*
 * Copyright 2015-2026 Den Haag, Ritense, the Netherlands.
 *
 * Licensed under EUPL, Version 1.2 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * https://joinup.ec.europa.eu/collection/eupl/eupl-text-eupl-12
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" basis,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
import {
  AppContext,
  Layout,
  PortalLink,
} from "@nl-portal/nl-portal-user-interface";
import { paths } from "../constants/paths";
import { useContext } from "react";
import { HeaderLogo } from "./HeaderLogo.tsx";

const CustomLayout = () => {
  const { features } = useContext(AppContext);
  const logoUrl = features?.theme.logo;

  const logo = {
    href: paths.overview,
    children: logoUrl ? <img src={logoUrl} alt="logo" /> : <HeaderLogo />,
    "aria-label": "NL Portal",
    Link: PortalLink,
  };

  return <Layout paths={paths} headerLogo={logo} />;
};

export default CustomLayout;
